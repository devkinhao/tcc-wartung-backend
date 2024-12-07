CREATE OR REPLACE FUNCTION public.set_data_insercao_empresa() 
RETURNS trigger AS $$
BEGIN
    NEW.DAT_INSERCAO_EMPRESA = NOW();  
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER after_insert_empresa
AFTER INSERT ON public.EMPRESA
FOR EACH ROW
EXECUTE FUNCTION public.set_data_insercao_empresa();

CREATE OR REPLACE FUNCTION public.set_data_alteracao_empresa() 
RETURNS trigger AS $$
BEGIN
    NEW.DAT_ALTERACAO_EMPRESA = NOW();  
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER after_update_empresa
AFTER UPDATE ON public.EMPRESA
FOR EACH ROW
EXECUTE FUNCTION public.set_data_alteracao_empresa();
